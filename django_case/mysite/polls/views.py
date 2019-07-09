# -*- coding: utf-8 -*-
from __future__ import unicode_literals
from django.template import loader
from django.shortcuts import render
# from django.shortcuts import render
# Create your views here.
from django.http import HttpResponse
from django.template.loader import get_template
import datetime
from django.db import models
# def index(request):
#     return HttpResponse("Hello, world. You're at the polls index.")

from .models import Question
from .models import ContactForm

# def index(request):
#     latest_question_list = Question.objects.order_by('-pub_date')[:5]
#     output = ', '.join([q.question_text for q in latest_question_list])
#     return HttpResponse(output)
#     



def index(request):
    latest_question_list = Question.objects.order_by('-pub_date')[:5]
    template = loader.get_template('polls/index.html')
    context = {
        'latest_question_list': latest_question_list,
    }


    return HttpResponse(template.render(context, request))



def index(request):
    latest_question_list = Question.objects.order_by('-pub_date')[:5] 
    context = {'latest_question_list': latest_question_list}
    return render(request, 'polls/index.html', context)


def vote(request, question_id):
    question = get_object_or_404(Question, pk=question_id)
    try:
        selected_choice = question.choice_set.get(pk=request.POST['choice'])
    except (KeyError, Choice.DoesNotExist):
        # Redisplay the question voting form.
        return render(request, 'polls/detail.html', {
            'question': question,
            'error_message': "You didn't select a choice.",
        })
    else:
        selected_choice.votes += 1
        selected_choice.save()
        # Always return an HttpResponseRedirect after successfully dealing
        # with POST data. This prevents data from being posted twice if a
        # user hits the Back button.
        return HttpResponseRedirect(reverse('polls:results', args=(question.id,)))




from django.http import HttpResponseRedirect
from django.shortcuts import get_object_or_404, render
from django.urls import reverse
from django.views import generic

from .models import Choice, Question


class IndexView(generic.ListView):
    template_name = 'polls/index.html'
    context_object_name = 'latest_question_list'

    def get_queryset(self):
        """Return the last five published questions."""
        return Question.objects.order_by('-pub_date')[:5]


class DetailView(generic.DetailView):
    model = Question
    template_name = 'polls/detail.html'


class ResultsView(generic.DetailView):
    model = Question
    template_name = 'polls/results.html'


def vote(request, question_id):
    print ("nihao")


# ********************************
# template
# ********************************
from django.template.loader import get_template
from django.template import Context
def current_datetime(request):
    now = datetime.datetime.now()
    t = get_template('polls/current_datetime.html')
    contect = {'current_date': now}
    html = t.render(contect)
    return HttpResponse(html)

from django.shortcuts import render_to_response
def current_datetime1(request):
    now = datetime.datetime.now()
    context = {
        'ship_date': now,
        'person_name':'lilin',
        'company':'nokia'
    }
    # return render_to_response('polls/current_datetime.html', {'ship_date': now})
    return render_to_response('polls/current_datetime.html', context)


from django.shortcuts import render_to_response
def base_extend(request):
    now = datetime.datetime.now()
    context = {
        'current_date': now,
        'person_name':'lilin',
        'company':'nokia'
    }
    # return render_to_response('polls/current_datetime.html', {'ship_date': now})
    return render_to_response('polls/base_extend.html', context)


def display_from(request):
    values = request.META.items()
    context = {"context":values}
    return render_to_response('polls/form.html', context)

from django.core.mail import send_mail

def search_form(request,search):
    search=""
    error =False
    if 'search' in request.GET:
        search = request.GET['search']
        print ("==========",search)
        message = 'You searched for: %r' % request.GET['search']
    else:
        message = 'You submitted an empty form.'
        error = True
       
        print ("=======================error")
    polls_questions = Question.objects.filter(question_text__contains=search).values()[0]
    print ("================",polls_questions)
    context= polls_questions
    # context = {
    # "context":polls_questions,
    # 'error': error,
    # }
    subject="test django"
    message="successfully"
    # send_mail(
    #             subject,
    #             message,
    #             request.POST.get('email', 'lin.2.li@nokia-sbell.com'),
    #             ['lin.2.li@nokia-sbell.com'],
    #         )

    return render_to_response('polls/form.html', context)



def contact(request):
    if request.method == 'POST':
        form = ContactForm(request.POST)
        if form.is_valid():
            cd = form.cleaned_data
            send_mail(
                cd['subject'],
                cd['message'],
                cd.get('email', 'noreply@example.com'),
                ['siteowner@example.com'],
            )
            return HttpResponseRedirect('/contact/thanks/')
    else:
        form = ContactForm(
            initial={'subject': 'I love your site!'}
        )
    return render_to_response('polls/contact_form.html', {'form': form})

def display_tags(request):
    
    return render_to_response("polls/template_tags.html")