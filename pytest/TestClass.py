
# pytest  TestClass.py::TestClass::test_two -n 2 --reruns 2 --html=./report.html -s
import pytest
class TestClass:  
	def test_one(self):  
		x = "this"  
		assert 'h' in x  

	def test_two(self):  
		x = "hello" 
		print("[debug]")
		assert hasattr(x, 'check') 

	def test_three(self):  
		x = "hello"  
		assert hasattr(x, 'hello') 


	@pytest.fixture
	def error_fixture(self):
		assert 0


	def test_ok(self):
		print("ok")


	def test_fail(self):
		assert 0


	def test_error(self,error_fixture):
		pass


	def test_skip(self):
		pytest.skip("skipping this test")


	def test_xfail(self):
		pytest.xfail("xfailing this test")


	@pytest.mark.xfail(reason="always xfail")
	def test_xpass(self):
		pass